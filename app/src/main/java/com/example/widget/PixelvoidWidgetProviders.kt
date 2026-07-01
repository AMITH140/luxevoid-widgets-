package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.R

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BatteryWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { ifilter ->
            context.registerReceiver(null, ifilter)
        }
        val status: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging: Boolean = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level != -1 && scale != -1 && scale != 0) (level * 100 / scale.toFloat()).toInt() else 100

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_battery)
            
            views.setTextViewText(R.id.batteryLevelSmall, "$batteryPct%")
            views.setTextViewText(R.id.batteryLevelLarge, "$batteryPct%")
            views.setProgressBar(R.id.batteryProgress, 100, batteryPct, false)
            
            views.setTextViewText(R.id.batteryStatus, if(isCharging) "CHARGING" else "DISCHARGING")
            views.setTextViewText(R.id.batteryPower, if(isCharging) "AC POWER" else "ON BATTERY")
            
            val timeRemainingMinutes = if (isCharging) (100 - batteryPct) * 2 else batteryPct * 4
            val hours = timeRemainingMinutes / 60
            val minutes = timeRemainingMinutes % 60
            views.setTextViewText(R.id.batteryTime, "${hours}H ${minutes}M")
            
            val intent = android.content.Intent(context, com.example.MainActivity::class.java)
            val pendingIntent = android.app.PendingIntent.getActivity(
                context, appWidgetId, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class MoonWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_moon)
            
            val intent = android.content.Intent(context, com.example.MainActivity::class.java)
            val pendingIntent = android.app.PendingIntent.getActivity(
                context, appWidgetId, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class MusicWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.example.UPDATE_MUSIC_WIDGET") {
            val title = intent.getStringExtra("TITLE") ?: "NO MEDIA"
            val artist = intent.getStringExtra("ARTIST") ?: "--"
            val isPlaying = intent.getBooleanExtra("IS_PLAYING", false)
            val progress = intent.getLongExtra("PROGRESS", 0L)
            val duration = intent.getLongExtra("DURATION", 100L)
            
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = android.content.ComponentName(context, MusicWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            
            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_music)
                views.setTextViewText(R.id.songTitle, title)
                views.setTextViewText(R.id.songArtist, artist)
                
                val progressPct = if (duration > 0) (progress * 100 / duration).toInt() else 0
                views.setProgressBar(R.id.musicProgress, 100, progressPct, false)
                
                if (isPlaying) {
                    views.setImageViewResource(R.id.playPauseIcon, R.drawable.ic_pause)
                } else {
                    views.setImageViewResource(R.id.playPauseIcon, R.drawable.ic_play)
                }
                
                // Set pending intents for controls
                views.setOnClickPendingIntent(R.id.btnPlayPause, getPendingIntent(context, "TOGGLE"))
                views.setOnClickPendingIntent(R.id.btnNext, getPendingIntent(context, "NEXT"))
                views.setOnClickPendingIntent(R.id.btnPrev, getPendingIntent(context, "PREV"))
                
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        } else if (intent.action == "com.example.MUSIC_CONTROL") {
            val command = intent.getStringExtra("COMMAND")
            val serviceIntent = Intent("com.example.SERVICE_MUSIC_CONTROL").apply {
                putExtra("COMMAND", command)
            }
            context.sendBroadcast(serviceIntent)
        }
    }
    
    private fun getPendingIntent(context: Context, command: String): android.app.PendingIntent {
        val intent = Intent(context, MusicWidgetProvider::class.java).apply {
            action = "com.example.MUSIC_CONTROL"
            putExtra("COMMAND", command)
        }
        return android.app.PendingIntent.getBroadcast(
            context, command.hashCode(), intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        // Initial state is updated via broadcast when service connects
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_music)
            
            views.setOnClickPendingIntent(R.id.btnPlayPause, getPendingIntent(context, "TOGGLE"))
            views.setOnClickPendingIntent(R.id.btnNext, getPendingIntent(context, "NEXT"))
            views.setOnClickPendingIntent(R.id.btnPrev, getPendingIntent(context, "PREV"))
            
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class SunWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_sun)
            
            val intent = android.content.Intent(context, com.example.MainActivity::class.java)
            val pendingIntent = android.app.PendingIntent.getActivity(
                context, appWidgetId, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class ClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            
            val intent = android.content.Intent(context, com.example.MainActivity::class.java)
            val pendingIntent = android.app.PendingIntent.getActivity(
                context, appWidgetId, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class StatsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val stat = android.os.StatFs(android.os.Environment.getDataDirectory().path)
        val totalStorage = stat.totalBytes / (1024 * 1024 * 1024)
        val availableStorage = stat.availableBytes / (1024 * 1024 * 1024)
        val usedStorage = totalStorage - availableStorage
        val storagePct = if (totalStorage > 0) (usedStorage * 100 / totalStorage).toInt() else 0
        
        val activityManager = try {
            context.applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
        } catch (t: Throwable) {
            context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
        }
        val memoryInfo = android.app.ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memoryInfo)
        
        val totalRamGb = if (activityManager != null) memoryInfo.totalMem / (1024f * 1024f * 1024f) else 0f
        val availRamGb = if (activityManager != null) memoryInfo.availMem / (1024f * 1024f * 1024f) else 0f
        val usedRamGb = totalRamGb - availRamGb
        val ramPct = if (totalRamGb > 0) (usedRamGb * 100 / totalRamGb).toInt() else 0
        val df = java.text.DecimalFormat("#.0")

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_stats)
            
            views.setTextViewText(R.id.storageStats, "${usedStorage}GB / ${totalStorage}GB")
            views.setProgressBar(R.id.storageProgress, 100, storagePct, false)
            
            views.setTextViewText(R.id.ramStats, "${df.format(usedRamGb)}GB / ${df.format(totalRamGb)}GB")
            views.setProgressBar(R.id.ramProgress, 100, ramPct, false)
            
            val intent = android.content.Intent(context, com.example.MainActivity::class.java)
            val pendingIntent = android.app.PendingIntent.getActivity(
                context, appWidgetId, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class ChronosWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val randomTemp = (20..35).random()
        val icons = listOf(R.drawable.ic_cloud, R.drawable.ic_moon)
        
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_chronos)
            
            val randomIcon = icons.random()
            views.setImageViewResource(R.id.chronosWeatherIcon, randomIcon)
            views.setTextViewText(R.id.chronosWeatherTemp, "${randomTemp}°C")
            
            val intent = android.content.Intent(context, com.example.MainActivity::class.java)
            val pendingIntent = android.app.PendingIntent.getActivity(
                context, appWidgetId, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class WeatherWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val randomTemp = (20..35).random()
        val conditions = listOf("SUNNY", "CLOUDY", "PARTLY CLOUDY", "CLEAR")
        val condition = conditions.random()
        
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_weather)
            
            views.setTextViewText(R.id.weatherTemp, "$randomTemp°")
            views.setTextViewText(R.id.weatherCondition, condition)
            views.setTextViewText(R.id.weatherFeelsLike, "${randomTemp + 2}°")
            views.setTextViewText(R.id.weatherHigh, "${randomTemp + 3}°")
            views.setTextViewText(R.id.weatherLow, "${randomTemp - 4}°")
            
            val intent = android.content.Intent(context, com.example.MainActivity::class.java)
            val pendingIntent = android.app.PendingIntent.getActivity(
                context, appWidgetId, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
