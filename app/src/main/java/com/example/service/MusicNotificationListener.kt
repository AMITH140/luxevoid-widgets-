package com.example.service
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.media.session.MediaController
import android.media.session.PlaybackState
import android.content.Context
import android.content.ComponentName
import android.content.Intent
import android.appwidget.AppWidgetManager
import android.util.Log
import com.example.widget.MusicWidgetProvider
import android.view.KeyEvent

class MusicNotificationListener : NotificationListenerService() {
    private var currentController: MediaController? = null

    private val callback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            updateWidget()
        }
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            updateWidget()
        }
    }

    private val controlReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val command = intent?.getStringExtra("COMMAND")
            if (command != null && currentController != null) {
                when (command) {
                    "TOGGLE" -> {
                        val state = currentController?.playbackState?.state
                        if (state == PlaybackState.STATE_PLAYING) {
                            currentController?.transportControls?.pause()
                        } else {
                            currentController?.transportControls?.play()
                        }
                    }
                    "NEXT" -> currentController?.transportControls?.skipToNext()
                    "PREV" -> currentController?.transportControls?.skipToPrevious()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return super.onStartCommand(intent, flags, startId)
    }

    private val systemReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            context?.let { ctx ->
                val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(ctx)
                
                // Update Battery
                val batteryComponent = ComponentName(ctx, com.example.widget.BatteryWidgetProvider::class.java)
                val batteryIds = appWidgetManager.getAppWidgetIds(batteryComponent)
                if (batteryIds.isNotEmpty()) {
                    com.example.widget.BatteryWidgetProvider().onUpdate(ctx, appWidgetManager, batteryIds)
                }

                // Update Stats
                val statsComponent = ComponentName(ctx, com.example.widget.StatsWidgetProvider::class.java)
                val statsIds = appWidgetManager.getAppWidgetIds(statsComponent)
                if (statsIds.isNotEmpty()) {
                    com.example.widget.StatsWidgetProvider().onUpdate(ctx, appWidgetManager, statsIds)
                }
                
                // Update Chronos
                val chronosComponent = ComponentName(ctx, com.example.widget.ChronosWidgetProvider::class.java)
                val chronosIds = appWidgetManager.getAppWidgetIds(chronosComponent)
                if (chronosIds.isNotEmpty()) {
                    com.example.widget.ChronosWidgetProvider().onUpdate(ctx, appWidgetManager, chronosIds)
                }
                
                // Update Weather
                val weatherComponent = ComponentName(ctx, com.example.widget.WeatherWidgetProvider::class.java)
                val weatherIds = appWidgetManager.getAppWidgetIds(weatherComponent)
                if (weatherIds.isNotEmpty()) {
                    com.example.widget.WeatherWidgetProvider().onUpdate(ctx, appWidgetManager, weatherIds)
                }
                
                // Update Moon
                val moonComponent = ComponentName(ctx, com.example.widget.MoonWidgetProvider::class.java)
                val moonIds = appWidgetManager.getAppWidgetIds(moonComponent)
                if (moonIds.isNotEmpty()) {
                    com.example.widget.MoonWidgetProvider().onUpdate(ctx, appWidgetManager, moonIds)
                }
            }
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        androidx.core.content.ContextCompat.registerReceiver(
            this,
            controlReceiver,
            android.content.IntentFilter("com.example.SERVICE_MUSIC_CONTROL"),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
        
        val sysFilter = android.content.IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        androidx.core.content.ContextCompat.registerReceiver(
            this,
            systemReceiver,
            sysFilter,
            androidx.core.content.ContextCompat.RECEIVER_EXPORTED
        )

        val mediaSessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        if (mediaSessionManager == null) return
        val componentName = ComponentName(this, MusicNotificationListener::class.java)
        
        try {
            mediaSessionManager.addOnActiveSessionsChangedListener({ controllers ->
                handleControllers(controllers)
            }, componentName)
            
            handleControllers(mediaSessionManager.getActiveSessions(componentName))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        try {
            unregisterReceiver(controlReceiver)
            unregisterReceiver(systemReceiver)
        } catch (e: Exception) {}
    }

    private fun handleControllers(controllers: List<MediaController>?) {
        currentController?.unregisterCallback(callback)
        currentController = controllers?.firstOrNull()
        currentController?.registerCallback(callback)
        updateWidget()
    }

    private fun updateWidget() {
        val metadata = currentController?.metadata
        val state = currentController?.playbackState
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "NO MEDIA"
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: "--"
        val isPlaying = state?.state == PlaybackState.STATE_PLAYING
        val progress = state?.position ?: 0L
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 100L
        
        val intent = Intent(this, MusicWidgetProvider::class.java).apply {
            action = "com.example.UPDATE_MUSIC_WIDGET"
            putExtra("TITLE", title)
            putExtra("ARTIST", artist)
            putExtra("IS_PLAYING", isPlaying)
            putExtra("PROGRESS", progress)
            putExtra("DURATION", duration)
        }
        sendBroadcast(intent)
    }
}
