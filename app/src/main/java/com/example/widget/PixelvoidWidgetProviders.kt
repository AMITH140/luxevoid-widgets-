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
        val batteryStatus: Intent? = try {
            IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { ifilter ->
                context.applicationContext.registerReceiver(null, ifilter)
            }
        } catch (t: Throwable) { null }
        val status: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging: Boolean = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level != -1 && scale != -1 && scale != 0) (level * 100 / scale.toFloat()).toInt() else 100

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_battery)
            
            views.setImageViewBitmap(R.id.batteryLevelSmall, TextToBitmapUtil.getTextBitmap(context, "$batteryPct%", 40f, android.graphics.Color.parseColor("#FFFFFF")))
            views.setImageViewBitmap(R.id.batteryLevelLarge, TextToBitmapUtil.getTextBitmap(context, "$batteryPct%", 36f, android.graphics.Color.parseColor("#FFFFFF")))
            views.setProgressBar(R.id.batteryProgress, 100, batteryPct, false)
            
            views.setImageViewBitmap(R.id.batteryStatus, TextToBitmapUtil.getTextBitmap(context, if(isCharging) "CHARGING" else "DISCHARGING", 12f, android.graphics.Color.parseColor("#FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.batteryPower, TextToBitmapUtil.getTextBitmap(context, if(isCharging) "AC POWER" else "ON BATTERY", 12f, android.graphics.Color.parseColor("#FFFFFF"), 0.2f))
            
            val timeRemainingMinutes = if (isCharging) (100 - batteryPct) * 2 else batteryPct * 4
            val hours = timeRemainingMinutes / 60
            val minutes = timeRemainingMinutes % 60
            views.setImageViewBitmap(R.id.batteryTime, TextToBitmapUtil.getTextBitmap(context, "${hours}H ${minutes}M", 12f, android.graphics.Color.parseColor("#FFFFFF"), 0.2f))
            
            views.setImageViewBitmap(R.id.static_text_1, TextToBitmapUtil.getTextBitmap(context, "BATTERY", 10f, android.graphics.Color.parseColor("#FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.static_text_2, TextToBitmapUtil.getTextBitmap(context, "BATTERY STATUS", 10f, android.graphics.Color.parseColor("#FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.static_text_3, TextToBitmapUtil.getTextBitmap(context, "TIME LEFT", 12f, android.graphics.Color.parseColor("#FFFFFF"), 0.2f))
            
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
            views.setImageViewBitmap(R.id.moonPhase, TextToBitmapUtil.getTextBitmap(context, "WAXING CRESCENT", 14f, android.graphics.Color.parseColor("#FFFFFF"), 0.1f))
            views.setImageViewBitmap(R.id.moonIllumination, TextToBitmapUtil.getTextBitmap(context, "ILLUMINATION 34%", 10f, android.graphics.Color.parseColor("#80FFFFFF"), 0.2f))
            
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
                views.setImageViewBitmap(R.id.songTitle, TextToBitmapUtil.getTextBitmap(context, title, 20f, android.graphics.Color.parseColor("#FFFFFF")))
                views.setImageViewBitmap(R.id.songArtist, TextToBitmapUtil.getTextBitmap(context, artist, 10f, android.graphics.Color.parseColor("#80FFFFFF")))
                views.setImageViewBitmap(R.id.static_text_6, TextToBitmapUtil.getTextBitmap(context, "1:24", 8f, android.graphics.Color.parseColor("#80FFFFFF")))
                views.setImageViewBitmap(R.id.static_text_7, TextToBitmapUtil.getTextBitmap(context, "4:35", 8f, android.graphics.Color.parseColor("#80FFFFFF")))
                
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
            views.setImageViewBitmap(R.id.static_text_6, TextToBitmapUtil.getTextBitmap(context, "1:24", 8f, android.graphics.Color.parseColor("#80FFFFFF")))
            views.setImageViewBitmap(R.id.static_text_7, TextToBitmapUtil.getTextBitmap(context, "4:35", 8f, android.graphics.Color.parseColor("#80FFFFFF")))
            
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class SunWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_sun)
            
            views.setImageViewBitmap(R.id.static_text_11, TextToBitmapUtil.getTextBitmap(context, "SUNRISE & SUNSET", 12f, android.graphics.Color.parseColor("#FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.static_text_12, TextToBitmapUtil.getTextBitmap(context, "SUNRISE", 10f, android.graphics.Color.parseColor("#80FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.sunriseTime, TextToBitmapUtil.getTextBitmap(context, "06:24 AM", 16f, android.graphics.Color.parseColor("#FFFFFF")))
            views.setImageViewBitmap(R.id.static_text_13, TextToBitmapUtil.getTextBitmap(context, "SUNSET", 10f, android.graphics.Color.parseColor("#80FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.sunsetTime, TextToBitmapUtil.getTextBitmap(context, "07:42 PM", 16f, android.graphics.Color.parseColor("#FFFFFF")))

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
            
            views.setImageViewBitmap(R.id.static_text_5, TextToBitmapUtil.getTextBitmap(context, "28°", 14f, android.graphics.Color.parseColor("#FFFFFF")))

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
            
            views.setImageViewBitmap(R.id.static_text_8, TextToBitmapUtil.getTextBitmap(context, "SYSTEM STATS", 12f, android.graphics.Color.parseColor("#FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.static_text_9, TextToBitmapUtil.getTextBitmap(context, "STORAGE", 10f, android.graphics.Color.parseColor("#80FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.storageStats, TextToBitmapUtil.getTextBitmap(context, "${usedStorage}GB / ${totalStorage}GB", 12f, android.graphics.Color.parseColor("#FFFFFF")))
            views.setProgressBar(R.id.storageProgress, 100, storagePct, false)
            
            views.setImageViewBitmap(R.id.static_text_10, TextToBitmapUtil.getTextBitmap(context, "MEMORY", 10f, android.graphics.Color.parseColor("#80FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.ramStats, TextToBitmapUtil.getTextBitmap(context, "${df.format(usedRamGb)}GB / ${df.format(totalRamGb)}GB", 12f, android.graphics.Color.parseColor("#FFFFFF")))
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
            
            views.setImageViewBitmap(R.id.static_text_4, TextToBitmapUtil.getTextBitmap(context, "|", 18f, android.graphics.Color.parseColor("#80FFFFFF")))
            val randomIcon = icons.random()
            views.setImageViewResource(R.id.chronosWeatherIcon, randomIcon)
            views.setImageViewBitmap(R.id.chronosWeatherTemp, TextToBitmapUtil.getTextBitmap(context, "${randomTemp}°C", 18f, android.graphics.Color.parseColor("#FFFFFF")))
            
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
            
            views.setImageViewBitmap(R.id.weatherTemp, TextToBitmapUtil.getTextBitmap(context, "$randomTemp°", 48f, android.graphics.Color.parseColor("#FFFFFF")))
            views.setImageViewBitmap(R.id.weatherCondition, TextToBitmapUtil.getTextBitmap(context, condition, 14f, android.graphics.Color.parseColor("#FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.static_text_14, TextToBitmapUtil.getTextBitmap(context, "FEELS LIKE", 10f, android.graphics.Color.parseColor("#80FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.weatherFeelsLike, TextToBitmapUtil.getTextBitmap(context, "${randomTemp + 2}°", 16f, android.graphics.Color.parseColor("#FFFFFF")))
            views.setImageViewBitmap(R.id.static_text_15, TextToBitmapUtil.getTextBitmap(context, "HIGH", 10f, android.graphics.Color.parseColor("#80FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.weatherHigh, TextToBitmapUtil.getTextBitmap(context, "${randomTemp + 3}°", 16f, android.graphics.Color.parseColor("#FFFFFF")))
            views.setImageViewBitmap(R.id.static_text_16, TextToBitmapUtil.getTextBitmap(context, "LOW", 10f, android.graphics.Color.parseColor("#80FFFFFF"), 0.2f))
            views.setImageViewBitmap(R.id.weatherLow, TextToBitmapUtil.getTextBitmap(context, "${randomTemp - 4}°", 16f, android.graphics.Color.parseColor("#FFFFFF")))
            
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
